'use strict';

$(function () {
    const page = $('body').data('page');
    const modal = new bootstrap.Modal(document.getElementById('editor'));
    const f = (key, label, type = 'text', rules = {}) => ({key, label, type, ...rules});
    const refField = (key, label, reference) => f(key, label, 'select', {required:true, reference});
    const employeeField = (key, label, displayKey) => f(key, label, 'text', {readOnly:true, displayKey});
    const date = (key, label, required = true) => f(key, label, 'date', {required});
    const rate = f('rate', 'Ставка', 'number', {required:true, min:0, step:'0.0001'});
    const year = f('year', 'Год', 'number', {required:true, min:1900, step:1});
    const nameFields = [f('name','Наименование','text',{required:true,maxlength:100}), f('description','Описание','text',{maxlength:250})];
    const roleNames = {ADMIN:'Администратор', INSPECTOR:'Инспектор', CALCULATOR:'Расчётчик'};
    const schemas = {
        taxpayers: {title:'Налогоплательщики', role:'INSPECTOR', fields:[f('inn','ИНН','text',{required:true,pattern:'[0-9]{12}',maxlength:12}),f('lastName','Фамилия','text',{required:true,maxlength:50}),f('firstName','Имя','text',{required:true,maxlength:50}),f('middleName','Отчество','text',{maxlength:50}),date('birthDate','Дата рождения')]},
        objects: {title:'Объекты', role:'INSPECTOR', fields:[refField('taxpayerId','Налогоплательщик','taxpayers'),refField('typeId','Тип объекта','object-types'),f('cadastralNumber','Кадастровый номер','text',{maxlength:50}),f('registrationNumber','Регистрационный номер','text',{maxlength:50}),f('taxBase','Налоговая база','number',{required:true,min:0,step:'0.01'}),date('registrationDate','Дата регистрации'),employeeField('inspectorId','Инспектор','inspectorName')]},
        benefits: {title:'Льготы', role:'INSPECTOR', fields:[refField('taxpayerId','Налогоплательщик','taxpayers'),refField('taxTypeId','Вид налога','tax-types'),refField('benefitTypeId','Тип льготы','benefit-types'),f('reductionPercent','Снижение, %','number',{required:true,min:0,max:100,step:'0.01'}),date('startDate','Дата начала'),date('endDate','Дата окончания',false),employeeField('inspectorId','Инспектор','inspectorName')]},
        'object-types': {title:'Типы объектов', role:'ADMIN', fields:[...nameFields,refField('taxTypeId','Вид налога','tax-types')]},
        'tax-types': {title:'Виды налогов', role:'ADMIN', fields:[nameFields[0],rate,nameFields[1]]},
        'benefit-types': {title:'Типы льгот', role:'ADMIN', fields:nameFields},
        'tax-rates': {title:'Налоговые ставки', role:'CALCULATOR', fields:[refField('taxTypeId','Вид налога','tax-types'),year,rate]},
        charges: {title:'Начисления', role:'ADMIN', fields:[employeeField('calculatorId','Расчётчик','calculatorName'),refField('objectId','Объект','objects'),refField('taxTypeId','Вид налога','tax-types'),year,f('amount','Сумма','number',{required:true,min:0,max:'9999999999999.99',step:'0.01'}),f('createdAt','Создано','text',{readOnly:true})]},
        users: {title:'Пользователи', role:'ADMIN', fields:[f('username','Логин','text',{required:true,maxlength:50}),f('lastName','Фамилия','text',{required:true,maxlength:50}),f('firstName','Имя','text',{required:true,maxlength:50}),f('middleName','Отчество','text',{maxlength:50}),f('role','Роль','select',{required:true,options:Object.keys(roleNames)}),f('password','Пароль','password',{minlength:8,maxlength:72,writeOnly:true})]}
    };
    const filterFields = {taxpayers:['birthDate'],objects:['taxpayerId','typeId'],benefits:['taxpayerId','taxTypeId','benefitTypeId'],charges:['year','taxTypeId','calculatorId'],'tax-rates':['year','taxTypeId'],'object-types':['taxTypeId'],users:['role']};
    const roles = $('[data-role]').map(function(){ return $(this).data('role'); }).get();
    let editing = null, loadId = 0, references = {}, table = null;
    const access = role => roles.includes(role);
    const canWrite = key => access('ADMIN') || access(schemas[key].role);
    const canDelete = key => canWrite(key) && key !== 'charges' && schemas[key].role !== 'INSPECTOR';
    const element = (tag, text, cls) => $('<' + tag + '>').addClass(cls || '').text(text ?? '');
    const button = (text, fn, cls = 'btn-outline-secondary') => element('button', text, 'btn ' + cls).attr('type','button').on('click',fn);
    function message(text = '', success = false, target = '#status') {
        $(target).text(text).prop('hidden',!text).toggleClass('alert-danger',!success).toggleClass('alert-success',success);
    }

    function list(data) {
        const rows = Array.isArray(data) ? data : data?.content;
        if (!Array.isArray(rows)) throw new Error('Сервер вернул неизвестный формат списка.');
        return rows;
    }

    async function loadDashboard() {
        const status = $('#dashboard-status');
        const summary = $('#dashboard-summary');
        try {
            const data = await api.request('/api/dashboard');
            const count = new Intl.NumberFormat('ru-RU');
            const amount = new Intl.NumberFormat('ru-RU', {minimumFractionDigits:2, maximumFractionDigits:2});
            summary.find('[data-metric]').each(function () {
                const metric = $(this).data('metric');
                $(this).text((metric === 'totalAmount' ? amount : count).format(data[metric]));
            });
            summary.prop('hidden',false);
            $('#connection').text('Подключено');
        } catch (error) {
            $('#connection').text('Ошибка загрузки');
            message(error.message);
        } finally {
            status.prop('hidden',true);
        }
    }

    async function loadReferences(key) {
        const keys = new Set(schemas[key].fields.map(field => field.reference).filter(Boolean));
        if (keys.has('objects')) keys.add('object-types');
        const entries = await Promise.all([...keys].map(async name => [name, list(await api.request('/api/' + name))]));
        return Object.fromEntries(entries);
    }

    function referenceLabel(reference, id) {
        const row = (references[reference] || []).find(item => String(item.id) === String(id));
        if (!row) return 'Связанная запись не найдена';
        if (reference === 'taxpayers') {
            return [row.lastName,row.firstName,row.middleName].filter(Boolean).join(' ') + ' (ИНН ' + row.inn + ')';
        }
        if (reference === 'objects') {
            return referenceLabel('object-types',row.typeId) + ' — ' + (row.cadastralNumber || row.registrationNumber || 'без номера');
        }
        return row.name;
    }

    function displayValue(field, row) {
        const value = row[field.key];
        if (value === null || value === undefined || value === '') return '—';
        if (field.displayKey) return row[field.displayKey] || '—';
        if (field.reference) return referenceLabel(field.reference,value);
        if (field.key === 'role') return roleNames[value] || value;
        return String(value);
    }

    async function load(key) {
        const serial = ++loadId;
        message();
        $('#generation-form').prop('hidden',key!=='charges');
        if (table) { table.destroy(); table = null; }
        $('.nav-pills button').each(function () {
            const active = $(this).data('key') === key;
            $(this).toggleClass('active',active).attr('aria-pressed',String(active));
        });
        $('#data-panel').empty().append(element('p','Загрузка…','text-secondary m-3'));
        try {
            const [data, related] = await Promise.all([api.request('/api/' + key),loadReferences(key)]);
            if (serial !== loadId) return false;
            const rows = list(data);
            references = related;
            renderTable(key,rows);
            $('#connection').text('Подключено');
            return true;
        } catch (error) {
            if (serial !== loadId) return false;
            $('#data-panel').empty().append(element('p','Данные не загружены.','text-secondary'),button('Повторить',()=>load(key)));
            $('#connection').text('Ошибка загрузки');
            message(error.message);
            return false;
        }
    }

    function renderTable(key, rows) {
        const schema = schemas[key], panel = $('#data-panel').empty();
        const actions = element('div',null,'d-flex flex-wrap gap-2').append(button('Обновить',()=>load(key)));
        if (canWrite(key)) actions.append(button('Добавить',()=>openEditor(key),'btn-primary'));
        panel.append(element('div',null,'d-flex justify-content-end flex-wrap gap-2 mb-3').append(actions));
        const fields=[f('id','ID','number'),...schema.fields.filter(item=>!item.writeOnly)];
        const filters = element('div',null,'filters');
        for (const filterKey of filterFields[key] || []) {
            const field = schema.fields.find(item=>item.key===filterKey), id='filter-'+filterKey;
            const select = element('select',null,'form-select').attr('id',id).append(element('option','Все').val(''));
            const values = [...new Set(rows.filter(row=>row[filterKey]!=null).map(row=>displayValue(field,row)))].sort((a,b)=>a.localeCompare(b,'ru',{numeric:true}));
            values.forEach(label=>select.append(element('option',label).val(label)));
            select.on('change',()=>table.column(fields.findIndex(item=>item.key===filterKey))
                .search(select.val()?'^'+$.fn.dataTable.util.escapeRegex(select.val())+'$':'',true,false).draw());
            filters.append(element('div',null,'filter-field').append(element('label',field.label,'form-label').attr('for',id),select));
        }
        if (filters.children().length) panel.append(filters);
        const columns = fields.map(field=>({title:field.label,data:null,render:(_,type,row)=>{
            if(type==='sort' && field.type==='number' && !field.reference) return row[field.key];
            const value=displayValue(field,row);
            return type==='display'?element('span',value).html():value;
        }}));
        if(canWrite(key)) columns.push({title:'Действия',data:null,orderable:false,searchable:false,
            defaultContent:'<button type="button" class="btn btn-sm btn-outline-secondary" data-action="edit">Изменить</button>' +
                (canDelete(key)?' <button type="button" class="btn btn-sm btn-outline-danger" data-action="delete">Удалить</button>':'')});
        const grid=element('table',null,'table table-hover align-middle text-nowrap w-100');
        panel.append(grid);
        table=grid.DataTable({data:rows,columns,scrollX:true,pageLength:10,order:[[0,'asc']],
            language:{search:'Поиск:',lengthMenu:'Показать _MENU_',info:'Записи _START_–_END_ из _TOTAL_',infoEmpty:'Нет записей',infoFiltered:'(из _MAX_)',zeroRecords:'Ничего не найдено',emptyTable:'Записей пока нет',paginate:{first:'Первая',last:'Последняя',next:'Далее',previous:'Назад'}}});
        grid.on('click','button[data-action]',function(){
            const row=table.row($(this).closest('tr')).data();
            if($(this).data('action')==='edit') openEditor(key,row); else remove(key,row);
        });
    }

    $('#generation-year').val(new Date().getFullYear());
    $('#generation-form').on('submit',async function(e){
            e.preventDefault();
            const year=Number($('#generation-year').val()), repeated=e.originalEvent?.submitter?.value==='recalculate';
            const buttons=$(this).find('button[type=submit]');
            if(repeated&&!confirm('Повторно рассчитать начисления за '+year+' год?')) return;
            buttons.prop('disabled',true);
            try {
                await api.request('/api/charges/generate',{method:'POST',body:{year}});
                if(await load('charges')) message(repeated?'Начисления пересчитаны.':'Начисления сформированы.',true);
            } catch(error) {message(error.message);}
            finally {buttons.prop('disabled',false);}
    });

    function openEditor(key, row = null) {
        editing={key,row};
        message('',false,'#editor-status');
        $('#editor-title').text(row?'Изменить запись':'Добавить запись');
        const fields=$('#editor-fields').empty();
        for(const field of schemas[key].fields){
            if(field.readOnly) continue;
            const id='field-'+field.key;
            let input;
            if(field.type==='select'){
                input=element('select',null,'form-select');
                if(field.reference){
                    input.append(element('option','Выберите запись').val(''));
                    (references[field.reference] || []).map(item=>[item.id,referenceLabel(field.reference,item.id)])
                        .sort((a,b)=>a[1].localeCompare(b[1],'ru',{numeric:true}))
                        .forEach(([value,label])=>input.append(element('option',label).val(value)));
                }else field.options.forEach(value=>input.append(element('option',roleNames[value]||value).val(value)));
            } else {
                input=element('input',null,'form-control').attr('type',field.type);
                for(const attr of ['min','max','step','minlength','maxlength','pattern']) if(field[attr]!==undefined) input.attr(attr,field[attr]);
            }
            input.attr({id,name:field.key}).prop('required',!!field.required||(field.writeOnly&&!row));
            if(row&&row[field.key]!=null&&!field.writeOnly) input.val(row[field.key]);
            if(row&&field.writeOnly) input.attr('placeholder','Оставить пустым, чтобы не менять');
            fields.append(element('div',null,'field').append(element('label',field.label,'form-label').attr('for',id),input));
        }
        modal.show();
    }

    $('#editor-form').on('submit',async function(e){
        e.preventDefault();
        if(!editing) return;
        const {key,row}=editing, payload={}, submit=$(this).find('[type=submit]');
        for(const field of schemas[key].fields){
            if(field.readOnly) continue;
            const value=$('#field-'+field.key).val();
            if(field.writeOnly&&!value&&row) continue;
            payload[field.key]=field.type==='number'||field.reference?(value===''||value===null?null:Number(value)):(value===''?null:value);
        }
        if(key==='objects'&&!payload.cadastralNumber&&!payload.registrationNumber){message('Укажите кадастровый или регистрационный номер.',false,'#editor-status');return;}
        if(key==='benefits'&&payload.endDate&&payload.endDate<payload.startDate){message('Дата окончания не может быть раньше даты начала.',false,'#editor-status');return;}
        submit.prop('disabled',true);
        try {
            await api.request('/api/'+key+(row?'/'+encodeURIComponent(row.id):''),{method:row?'PUT':'POST',body:payload});
            modal.hide();
            if(await load(key))message('Запись сохранена.',true);
        } catch(error){message(error.message,false,'#editor-status');}
        finally{submit.prop('disabled',false);}
    });

    async function remove(key,row){
        if(!confirm('Удалить запись ID '+row.id+'?'))return;
        try {
            await api.request('/api/'+key+'/'+encodeURIComponent(row.id),{method:'DELETE'});
            if(await load(key))message('Запись удалена.',true);
        } catch(error){message(error.message);}
    }

    $('#logout').on('click',async ()=>{
        try {await api.request('/api/auth/logout',{method:'POST'});api.resetToken();location.replace('/login.html');}
        catch(error){message(error.message);}
    });

    if(page==='dashboard'){
        loadDashboard();
    }else{
        const tabs=$('.nav-pills button[data-key]');
        tabs.on('click',function(){load($(this).data('key'));});
        if(tabs.length) load(tabs.first().data('key'));
    }
});
