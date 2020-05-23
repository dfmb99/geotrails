import React, {FC, useEffect, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {IdiomProps} from "../../../store/appStore";
import {Form, Button} from 'react-bootstrap';
import {docs} from "../../../http/http";
import './Docs.css'

interface IProps extends RouteComponentProps<any>, IdiomProps {
}

interface Object {
    name: string
    comment: string
    params: TParameter[]
}

interface TParameter {
    name: string
    type: string
    required: boolean
    comment: string
}

interface Method {
    name: string
    return: string
    async: boolean
    method: string
    path: string
    description: string
    params?: Parameter[]
    errors?: Error[]
    examples?: string[]
}

interface Parameter {
    type: string
    name: string
    stereotype?: string
    required?: boolean
    context: string
    value?: string
}

interface Error {
    code: number
    message: string
}

const Docs: FC<IProps> = () => {

    const server = 'https://geotrails.oa.r.appspot.com/'
    const [methods, setMethods] = useState<Method[]>([])
    const [objects, setObjects] = useState<Object[]>([])
    const [type, setType] = useState<string | undefined>(undefined)
    const [watch, setWatch] = useState<boolean>(false)

    const change = (event: any) => {
        setType(event.target.value)
    }

    useEffect(() => {
        if (type !== undefined) {
            docs(type).then(
                response => {
                    setMethods(JSON.parse(response.data))
                }
            )
            docs(type + 'Types').then(
                response => {
                    setObjects(JSON.parse(response.data))
                }
            )
        }
    }, [type])

    return (
        <div className='docs-wrapper'>
            <div className='docs-flex-wrapper'>
                <Form.Group className='docs-form-wrapper'>
                    <Form.Control as='select' custom onChange={change}>
                        <option disabled selected hidden value={undefined}>None</option>
                        <option value={"Users"}>Users</option>
                        <option value={"Paths"}>Paths</option>
                        <option value={"RiskZones"}>RiskZones</option>
                        <option value={"Comments"}>Comments</option>
                        <option value={"System"}>System</option>
                    </Form.Control>
                </Form.Group>
                <Button onClick={() => setWatch(!watch)} className='button-form-wrapper'>{watch ? 'Ver Docs' : 'Ver Tipos'}</Button>
            </div>
            {watch ?
                <>
                    {objects.map((o) => (
                        <div>
                            <p className='method-title'><span className='method-geo-green'>Nome: </span>{o.name}</p>
                            <p><span className='method-geo-green'>Detalhes: </span>{o.comment}</p>
                            <p className='method-geo-green'>Parâmetros: </p>
                            {o.params.map((p) => (
                                <li className='forward-wrapper'>
                                    {(p.required ? '(Obrigatório)' : '(Opcional)') +
                                    ' - ' + p.type + ' ' + p.name + ' - ' + p.comment}
                                </li>
                            ))}
                            <div className='divider-wrapper'/>
                        </div>
                    ))}
                </>
                 :
                <>
            {methods.map((method) => (
                <div>
                    <p className='method-title'>{method.name}</p>
                    <p><span className='method-geo-green'>{method.method + ' '}</span>{server + method.path}</p>
                    <p><span className='method-geo-green'>Return: '</span>{method.return}</p>
                    <p><span className='method-geo-green'>Descrição: </span>{method.description}</p>
                    {method.params !== undefined ?
                        <>
                            <p className='method-geo-green'>Parâmetros: </p>
                            {method.params.map((p) => (
                                <li className='forward-wrapper'>
                                    {(p.stereotype !== undefined ? '@' + p.stereotype + ' ' : '') + p.type + ' ' + p.name +
                                    ' - ' + p.context + (p.value === undefined ? '' : ' (valor default: ' + p.value + ')')}
                                </li>
                            ))}
                        </> : null}
                    {method.errors !== undefined ?
                        <>
                            <p className='method-geo-green'>Erros: </p>
                            {method.errors.map((e) => (
                                    <li className='forward-wrapper'>{e.code + ': ' + e.message}</li>
                                ))}
                        </> : null}
                    {method.examples !== undefined ?
                        <>
                        <p className='method-geo-green'>Exemplos: </p>
                        {method.examples.map((e) => (
                                <li className='forward-wrapper'>{e}</li>
                            ))}
                        </>: null}
                    <div className='divider-wrapper'/>
                </div>
            ))}
            </>}
        </div>
    );
}

export default Docs;
  