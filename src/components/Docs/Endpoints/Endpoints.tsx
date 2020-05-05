import React, {FC, useEffect, useState} from 'react';
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import './Endpoints.css'
import {FormControl, InputLabel, MenuItem, Select} from "@material-ui/core";
import {connect} from "react-redux";
import {RouteComponentProps} from "react-router";
import {docs} from "../../../http/http";

interface IProps extends RouteComponentProps<any>, IdiomProps {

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

const Endpoints: FC<IProps> = (props) => {

    const server = 'https://geotrails.oa.r.appspot.com/'
    const [methods, setMethods] = useState<Method[] | undefined>(undefined)
    const [type, setType] = useState<string | undefined>(undefined)

    const change = (event: React.ChangeEvent<{ value: unknown }>) => {
        setType(event.target.value as string)
    }

    useEffect(() => {
        if (type !== undefined)
            docs(type).then(
                response => {
                        setMethods(JSON.parse(response.data))
                }
            )
    }, [type])

    return (
        <div className='endpoints-super'>
            <div className='endpoints-wrapper'>
                <FormControl className='endpoints-form'>
                    <InputLabel id="demo-simple-select-label">Controller</InputLabel>
                    <Select placeholder={props.idiom.endpoints.select} value={type} onChange={change}>
                        <MenuItem value={'Users'}>{props.idiom.endpoints.users}</MenuItem>
                        <MenuItem value={'System'}>{props.idiom.endpoints.system}</MenuItem>
                        <MenuItem value={'Comments'}>{props.idiom.endpoints.comments}</MenuItem>
                        <MenuItem value={'Paths'}>{props.idiom.endpoints.paths}</MenuItem>
                        <MenuItem value={'RiskZones'}>{props.idiom.endpoints.riskZones}</MenuItem>
                    </Select>
                </FormControl>
                {methods === undefined ? null :
                    <>
                        {methods.map((method: Method) => (
                            <div className='method-wrapper'>
                                <span>{method.name}</span>
                                <div className='method-details-wrapper'>
                                    <span className='method-type-wrapper'>{method.method}</span>
                                    <span className='path-wrapper'>{server + method.path}</span>
                                    <span
                                        className='response-wrapper'>{props.idiom.endpoints.ret + method.return}</span>
                                </div>
                                <div className='description-wrapper'>
                                    <span style={{fontWeight: 'bold'}}>{props.idiom.endpoints.desc}</span>
                                    <span>{method.description}</span>
                                </div>
                                {method.params !== undefined ?
                                    <>
                                        <p className='method-param-desc'>{props.idiom.endpoints.parameters}</p>
                                        {method.params.map((p: Parameter) => (
                                            <li className='parameter-wrapper'>
                            <span
                                style={{fontStyle: 'italic'}}>{p.stereotype === undefined ? null : '@' + p.stereotype + ' '}</span>
                                                <span>{p.type + ' ' + p.name}</span>
                                                <li className='parameter-detail-wrapper'>{p.context}</li>
                                                {p.required !== undefined ?
                                                    <li className='parameter-detail-wrapper'>{props.idiom.endpoints.required +
                                                    (p.required ? props.idiom.endpoints.needed : props.idiom.endpoints.optional)}</li>
                                                    : null}
                                                {p.value !== undefined ?
                                                    <li className='parameter-detail-wrapper'>{props.idiom.endpoints.defValue + p.value + '.'}</li>
                                                    : null}
                                            </li>
                                        ))}
                                    </>
                                    : null}
                                {method.errors !== undefined ?
                                    <>
                                        <p className='method-param-desc'>{props.idiom.endpoints.errors}</p>
                                        {method.errors.map((err: Error) => (
                                            <li style={{
                                                textAlign: "left",
                                                margin: '0 4vw'
                                            }}>{err.code + ": " + err.message}</li>
                                        ))}
                                    </>
                                    : null}
                                {method.examples !== undefined ?
                                    <>
                                    <div style={{fontWeight: 'bold'}}>Exemplos</div>
                                    {method.examples.map((e) =>(
                                        <li style={{margin: '0 4vw'}}>{e}</li>
                                    ))}
                                    </>
                                : null}
                                <div style={{height: '4px', backgroundColor: 'black'}}/>
                            </div>
                        ))}
                    </>
                }
            </div>
        </div>
    )
}

export default connect(idiomToProps)(Endpoints)
  